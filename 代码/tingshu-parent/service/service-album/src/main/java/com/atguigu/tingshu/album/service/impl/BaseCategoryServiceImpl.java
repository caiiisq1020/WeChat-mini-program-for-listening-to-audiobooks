package com.atguigu.tingshu.album.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.mapper.*;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.model.album.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.aspectj.weaver.ast.Var;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@SuppressWarnings({"all"})
public class BaseCategoryServiceImpl extends ServiceImpl<BaseCategory1Mapper, BaseCategory1> implements BaseCategoryService {

	@Autowired
	private BaseCategory1Mapper baseCategory1Mapper;

	@Autowired
	private BaseCategory2Mapper baseCategory2Mapper;

	@Autowired
	private BaseCategory3Mapper baseCategory3Mapper;


	@Autowired
	private BaseCategoryViewMapper baseCategoryViewMapper;

	@Autowired
	private BaseAttributeMapper baseAttributeMapper;

	//根据一级分类Id 查询置顶频道页的三级分类列表
	@Override
	public List<BaseCategory3> selectTopBaseCategory3(Long category1Id) {
		//    # 第一步 根据一级分类id查询下面所有二级分类id
		//    SELECT bc.id FROM base_category2 bc WHERE bc.category1_id=1;
		//    # 101  102  103
		LambdaQueryWrapper<BaseCategory2> wrapper2 = new LambdaQueryWrapper<>();
		wrapper2.eq(BaseCategory2::getCategory1Id, category1Id);
		List<BaseCategory2> baseCategory2List = baseCategory2Mapper.selectList(wrapper2);
// baseCategory2List二级分类所有数据集合，获取所有二级分类id，构建新集合
		List<Long> category2IdList = baseCategory2List.stream().map(BaseCategory2::getId).collect(Collectors.toList());

		//    # 第二步 根据第一步查询出来所有二级分类id，查询下面三级分类数据，
		//    #         有条件是否置顶 is_top=1,
		//    SELECT * FROM base_category3 bc3 WHERE bc3.category2_id IN(101,102,103)
		//    AND  bc3.is_top=1  LIMIT 7
		LambdaQueryWrapper<BaseCategory3> wrapper3 = new LambdaQueryWrapper<>();
		wrapper3.in(BaseCategory3::getCategory2Id, category2IdList);
		wrapper3.eq(BaseCategory3::getIsTop,1);
		wrapper3.last(" limit 7");
		List<BaseCategory3> baseCategory3List = baseCategory3Mapper.selectList(wrapper3);
		return baseCategory3List;
	}

//	根据一级分类Id 获取全部数据
    @Override
    public JSONObject getBaseCategoryListByCategory1Id(Long category1Id) {
		//1 根据一级分类id查询一级分类数据
		// 把一级分类数据封装到JSONObject
		BaseCategory1 basebcategory1 = baseCategory1Mapper.selectById(category1Id);
		JSONObject category1 = new JSONObject();
		category1.put("categoryId",category1Id);
		category1.put("categoryName",basebcategory1.getName());
		//2 根据一级分类id查询下面所有二级和三级数据，查询视图实现
		LambdaQueryWrapper<BaseCategoryView> wrapper = new LambdaQueryWrapper<>();
		wrapper.eq(BaseCategoryView::getCategory1Id, category1Id);
		List<BaseCategoryView> baseCategoryViewList = baseCategoryViewMapper.selectList(wrapper);
		//3 把第二步查询数据，根据二级分类id进行分组，返回map集合
		//map的key是二级分类id，map的value是每组数据
		Map<Long, List<BaseCategoryView>> map = baseCategoryViewList.stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory2Id));
		//4 遍历map集合，封装二级分类数据，最终把二级集合放到一级分类里面
		//创建集合封装多个二级分类
		List<JSONObject> category2Child = new ArrayList<>();
		map.forEach((k, v) -> {
			Long categoryId2 = k;
			List<BaseCategoryView> baseCategoryViewList2 = v;
			//封装二级分类数据
			JSONObject category2 = new JSONObject();
			category2.put("categoryId",categoryId2);
			category2.put("categoryName",baseCategoryViewList2.get(0).getCategory2Name());
			//5 封装三级，把三级放到二级分类里面
			// List<BaseCategoryView> -- List<JSONObject>
			List<JSONObject> category3Child = new ArrayList<>();
			baseCategoryViewList2.stream().forEach(category3View->{
				JSONObject category3 = new JSONObject();
				category3.put("categoryId",category3View.getCategory3Id());
				category3.put("categoryName",category3View.getCategory3Name());
				category3Child.add(category3);
			});
			//把三级数据集合放到二级里面
			category2.put("categoryChild",category3Child);
			//多个二级分类放到集合里面
			category2Child.add(category2);
		});
		//把二级数据list集合放到一级分类里面
		category1.put("categoryChild",category2Child);

		return category1;
    }

    @Override
    public List<BaseCategory1> findAllCategory1() {
        return baseCategory1Mapper.selectList(null);
    }


    //查询所有分类
	@Override
	public List<JSONObject> getBaseCategoryList() {
		//1.把视图里所有分类查询出来，返回list
		List<BaseCategoryView> baseCategoryViewList = baseCategoryViewMapper.selectList(null);
		//2 创建list集合封装最终数据
		List<JSONObject> finalList = new ArrayList<>();

		//3 封装所有一级分类
		//把查询视图里面所有分类集合进行遍历，得到一级分类id，根据一级分类id进行分组
		//分组之后返回map集合
		// map的key：分组字段，一级分类id
		// map的value：每组里面所有数据集合
		Map<Long, List<BaseCategoryView>> map = baseCategoryViewList.stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory1Id));

		//for (Map.Entry<Long, List<BaseCategoryView>> entry : map.entrySet())
		//遍历map，
		map.forEach((k,v)->{
			Long categoryId1 = k; //一级分类id
			List<BaseCategoryView> baseCategoryViewList1 = v; //每组一级分类组所有数据集合

		//封装一级分类
			JSONObject jsonObject1 = new JSONObject();
			jsonObject1.put("categoryId",categoryId1);
			jsonObject1.put("categoryName",v.get(0).getCategory1Name());

		//封装二级分类
		//一级分类分组之后，每组里面集合，根据二级分类id分组
		// 一级分类每组集合 v  == baseCategoryViewList1
			Map<Long, List<BaseCategoryView>> map1 = baseCategoryViewList1.stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory2Id));

		//创建list集合，用于每个一级分类所有二级分类集合
			ArrayList<JSONObject> categoryChild2 = new ArrayList<>();
			map1.forEach((k1,v1)->{
				Long categoryId2 = k1;//二级分类id
				List<BaseCategoryView> baseCategoryViewList2 = v1;

				JSONObject jsonObject2 = new JSONObject();
				jsonObject2.put("categoryId",categoryId2);
				jsonObject2.put("categoryName",
						baseCategoryViewList2.get(0).getCategory2Name());

				// baseCategoryViewList2 = v1有二级下面所有三级分类
				// List<BaseCategoryView> --> List<JSONObject>
				List<JSONObject> categoryChild3 =
						baseCategoryViewList2.stream().map(baseCategoryView -> {
							JSONObject jsonObject3 = new JSONObject();
							jsonObject3.put("categoryId", baseCategoryView.getCategory3Id());
							jsonObject3.put("categoryName", baseCategoryView.getCategory3Name());
							return jsonObject3;
						}).collect(Collectors.toList());

				//把三级集合放到每个二级分类对象里面
				jsonObject2.put("categoryChild",categoryChild3);

				// 将二级分类对象添加到集合中
				categoryChild2.add(jsonObject2);
			});
			//把二级分类集合放到每个一级里面
			jsonObject1.put("categoryChild",categoryChild2);

//			把所有一级分类对象放到最终集合里面
			finalList.add(jsonObject1);
		});
		return finalList;
	}

	@Override
	public List<BaseAttribute> findAttribute(Long category1Id) {
		//调用mapper
		return baseAttributeMapper.selectAttribute(category1Id);
	}

	//根据三级分类id获取一级和二级id
	@Override
	public BaseCategoryView getCategoryView(Long category3Id) {
		BaseCategoryView baseCategoryView =
				baseCategoryViewMapper.selectById(category3Id);
		return baseCategoryView;
	}


}
